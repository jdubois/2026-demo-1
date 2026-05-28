import { describe, expect, it } from 'vitest'
import { mount } from '@vue/test-utils'

import StatusBadge from '../StatusBadge.vue'

describe('StatusBadge', () => {
  it('renders the label for a known status', () => {
    const wrapper = mount(StatusBadge, {
      props: {
        status: 'SHORTLISTED',
        statuses: [{ value: 'SHORTLISTED', label: 'Présélectionné' }],
      },
    })

    expect(wrapper.text()).toContain('Présélectionné')
  })
})
